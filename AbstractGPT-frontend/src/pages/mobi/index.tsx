import Mobi from '@mobi-aliyun/runtime-embed-react';

import React, { useState } from 'react';
import { Button, Drawer } from 'antd';

const App = () => {
  const [open, setOpen] = useState(false);

  const showDrawer = () => {
    setOpen(true);
  };

  const onClose = () => {
    setOpen(false);
  };

  return (
    <>
      <Button type="primary" onClick={showDrawer}>
        Open
      </Button>
      <Drawer
        title="AI助手"
        closable={{ 'aria-label': 'Close Button' }}
        onClose={onClose}
        open={open}
      >
        <Mobi src="https://runtime.mobiapp.cloud/174861027212666/apps/174866134069168/" />
      </Drawer>
    </>
  );
};

export default App;

